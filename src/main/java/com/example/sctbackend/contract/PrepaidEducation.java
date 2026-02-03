package com.example.sctbackend.contract;

import io.reactivex.Flowable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import org.web3j.abi.EventEncoder;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Bool;
import org.web3j.abi.datatypes.Event;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameter;
import org.web3j.protocol.core.RemoteCall;
import org.web3j.protocol.core.RemoteFunctionCall;
import org.web3j.protocol.core.methods.request.EthFilter;
import org.web3j.protocol.core.methods.response.BaseEventResponse;
import org.web3j.protocol.core.methods.response.Log;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tuples.generated.Tuple6;
import org.web3j.tx.Contract;
import org.web3j.tx.TransactionManager;
import org.web3j.tx.gas.ContractGasProvider;

/**
 * <p>Auto generated code.
 * <p><strong>Do not modify!</strong>
 * <p>Please use the <a href="https://docs.web3j.io/command_line.html">web3j command line tools</a>,
 * or the org.web3j.codegen.SolidityFunctionWrapperGenerator in the 
 * <a href="https://github.com/web3j/web3j/tree/master/codegen">codegen module</a> to update.
 *
 * <p>Generated with web3j version 4.9.8.
 */
@SuppressWarnings("rawtypes")
public class PrepaidEducation extends Contract {
    public static final String BINARY = "0x608060405234801561000f575f80fd5b5060405161120838038061120883398101604081905261002e916100af565b61003733610060565b60018055600280546001600160a01b0319166001600160a01b03929092169190911790556100dc565b5f80546001600160a01b038381166001600160a01b0319831681178455604051919092169283917f8be0079c531659141344cd1fd0a4f28419497f9722a3daafe3b4186f6b6457e09190a35050565b5f602082840312156100bf575f80fd5b81516001600160a01b03811681146100d5575f80fd5b9392505050565b61111f806100e95f395ff3fe6080604052600436106100bf575f3560e01c8063a6bdd8151161007c578063d3236b6911610057578063d3236b691461025c578063dd8fee141461027b578063f2fde38b1461029a578063fd95cc51146102b9575f80fd5b8063a6bdd8151461020b578063bf8a374a1461022a578063cd13193814610249575f80fd5b8063278ecde1146100c357806341262206146100e4578063715018a6146101125780637176f16f146101265780638da5cb5b1461014557806396f979d214610175575b5f80fd5b3480156100ce575f80fd5b506100e26100dd366004610f92565b610344565b005b3480156100ef575f80fd5b506100ff670de0b6b3a764000081565b6040519081526020015b60405180910390f35b34801561011d575f80fd5b506100e26104e9565b348015610131575f80fd5b506100e2610140366004610fc4565b6104fc565b348015610150575f80fd5b505f546001600160a01b03165b6040516001600160a01b039091168152602001610109565b348015610180575f80fd5b506101d361018f366004610f92565b600360208190525f9182526040909120805460018201546002830154938301546004909301549193909290916001600160a01b03811690600160a01b900460ff1686565b6040805196875260208701959095529385019290925260608401526001600160a01b03166080830152151560a082015260c001610109565b348015610216575f80fd5b506100e2610225366004610fec565b6107d1565b348015610235575f80fd5b506100ff610244366004610f92565b610a7f565b6100e2610257366004610f92565b610b43565b348015610267575f80fd5b506100e2610276366004611028565b610d64565b348015610286575f80fd5b5060025461015d906001600160a01b031681565b3480156102a5575f80fd5b506100e26102b436600461105a565b610e1b565b3480156102c4575f80fd5b506103156102d3366004610fc4565b600460208181525f9384526040808520909152918352912080546001820154600283015460038401549484015460059094015492949193909260ff9091169086565b6040805196875260208701959095529385019290925260608401521515608083015260a082015260c001610109565b61034c610e91565b335f9081526004602081815260408084208585529091529091209081015460ff166103ab5760405162461bcd60e51b815260206004820152600a6024820152694e6f742061637469766560b01b60448201526064015b60405180910390fd5b5f816003015482600201546103c09190611087565b90505f81116104085760405162461bcd60e51b8152602060048201526014602482015273139bc81c99599d5b9918589b1948185b5bdd5b9d60621b60448201526064016103a2565b60048201805460ff19169055600282015460038301556040515f90339083908381818185875af1925050503d805f811461045d576040519150601f19603f3d011682016040523d82523d5f602084013e610462565b606091505b50509050806104a35760405162461bcd60e51b815260206004820152600d60248201526c1499599d5b990819985a5b1959609a1b60448201526064016103a2565b604051828152849033907f93c496f36ecab5f5583f216646cac3acb12a63aeacddb1a9251ceb81f0ee36e79060200160405180910390a35050506104e660018055565b50565b6104f1610eea565b6104fa5f610f43565b565b610504610eea565b61050c610e91565b6001600160a01b038083165f9081526004602081815260408084208685528252808420600380845294829020825160c08101845281548152600182015494810194909452600281015492840192909252938101546060830152820154938416608082015260ff600160a01b9094048416151560a08201529082015491929091166105d85760405162461bcd60e51b815260206004820152601960248201527f4e6f7420656e726f6c6c6564206f722063616e63656c6c65640000000000000060448201526064016103a2565b80604001518260010154106106275760405162461bcd60e51b8152602060048201526015602482015274105b1b081b195cdcdbdb9cc818dbdb5c1b195d1959605a1b60448201526064016103a2565b6001826001015f82825461063b91906110a0565b90915550506060810151604082015160018401540361067757826003015483600201546106689190611087565b60048401805460ff1916905590505b80836003015f82825461068a91906110a0565b909155505060808201516040515f916001600160a01b03169083908381818185875af1925050503d805f81146106db576040519150601f19603f3d011682016040523d82523d5f602084013e6106e0565b606091505b50509050806107315760405162461bcd60e51b815260206004820152601b60248201527f5472616e7366657220746f206d65726368616e74206661696c6564000000000060448201526064016103a2565b84866001600160a01b03167f704a6d8e51cc37a7f29761caf0e68952c4a89bc8a854c7715c45f496b9b44d3c866001015460405161077191815260200190565b60405180910390a382608001516001600160a01b03167f221c08a06b07a64803b3787861a3f276212fcccb51c2e6234077a9b8cb13047a836040516107b891815260200190565b60405180910390a2505050506107cd60018055565b5050565b6107d9610eea565b5f848152600360205260409020541561082c5760405162461bcd60e51b8152602060048201526015602482015274436f7572736520616c72656164792065786973747360581b60448201526064016103a2565b5f83116108715760405162461bcd60e51b815260206004820152601360248201527204c6573736f6e73206d757374206265203e203606c1b60448201526064016103a2565b5f82116108b45760405162461bcd60e51b815260206004820152601160248201527005072696365206d757374206265203e203607c1b60448201526064016103a2565b6001600160a01b0381166109015760405162461bcd60e51b815260206004820152601460248201527313595c98da185b9d081a5cc81c995c5d5a5c995960621b60448201526064016103a2565b5f610914670de0b6b3a7640000846110b3565b905082610929670de0b6b3a7640000836110ca565b146109675760405162461bcd60e51b815260206004820152600e60248201526d5072696365206f766572666c6f7760901b60448201526064016103a2565b5f61097285836110ca565b90506040518060c00160405280878152602001838152602001868152602001828152602001846001600160a01b031681526020016001151581525060035f8881526020019081526020015f205f820151815f01556020820151816001015560408201518160020155606082015181600301556080820151816004015f6101000a8154816001600160a01b0302191690836001600160a01b0316021790555060a08201518160040160146101000a81548160ff021916908315150217905550905050826001600160a01b0316867fd5752151d5fdb631899f5c4c065a24fd8ab111096f119c44b3539965c4de0cd484604051610a6f91815260200190565b60405180910390a3505050505050565b5f818152600360208181526040808420815160c08101835281548082526001830154948201949094526002820154928101929092529283015460608201526004909201546001600160a01b0381166080840152600160a01b900460ff16151560a08301528203610b245760405162461bcd60e51b815260206004820152601060248201526f10dbdd5c9cd9481b9bdd08199bdd5b9960821b60448201526064016103a2565b670de0b6b3a76400008160200151610b3c91906110ca565b9392505050565b610b4b610e91565b5f81815260036020818152604092839020835160c081018552815481526001820154928101929092526002810154938201939093529082015460608201526004909101546001600160a01b0381166080830152600160a01b900460ff16151560a08201819052610bf15760405162461bcd60e51b8152602060048201526011602482015270436f75727365206e6f742061637469766560781b60448201526064016103a2565b335f908152600460208181526040808420868552909152909120015460ff1615610c505760405162461bcd60e51b815260206004820152601060248201526f105b1c9958591e48195b9c9bdb1b195960821b60448201526064016103a2565b80602001513414610ca35760405162461bcd60e51b815260206004820152601960248201527f496e636f72726563742043465820616d6f756e742073656e740000000000000060448201526064016103a2565b6040805160c0810182528381525f602080830182815234848601818152606086018581526001608088018181524260a08a0190815233808a526004808a528c8b208f8c528a52998c90209a518b559651928a019290925592516002890155905160038801559051948601805460ff1916951515959095179094559251600590940193909355925190815284927f4b71ef6d807a9a201a6f28d104a403722af74f85b8f2042a8d152bd2a78f5586910160405180910390a3506104e660018055565b610d6c610eea565b5f8281526003602052604081208054909103610dbd5760405162461bcd60e51b815260206004820152601060248201526f10dbdd5c9cd9481b9bdd08199bdd5b9960821b60448201526064016103a2565b600481018054831515600160a01b0260ff60a01b1990911617905560405183907fd8df091a46b7f30a953a2033fda083156567ac390c34a49d4d487880cc38a9cf90610e0e90851515815260200190565b60405180910390a2505050565b610e23610eea565b6001600160a01b038116610e885760405162461bcd60e51b815260206004820152602660248201527f4f776e61626c653a206e6577206f776e657220697320746865207a65726f206160448201526564647265737360d01b60648201526084016103a2565b6104e681610f43565b600260015403610ee35760405162461bcd60e51b815260206004820152601f60248201527f5265656e7472616e637947756172643a207265656e7472616e742063616c6c0060448201526064016103a2565b6002600155565b5f546001600160a01b031633146104fa5760405162461bcd60e51b815260206004820181905260248201527f4f776e61626c653a2063616c6c6572206973206e6f7420746865206f776e657260448201526064016103a2565b5f80546001600160a01b038381166001600160a01b0319831681178455604051919092169283917f8be0079c531659141344cd1fd0a4f28419497f9722a3daafe3b4186f6b6457e09190a35050565b5f60208284031215610fa2575f80fd5b5035919050565b80356001600160a01b0381168114610fbf575f80fd5b919050565b5f8060408385031215610fd5575f80fd5b610fde83610fa9565b946020939093013593505050565b5f805f8060808587031215610fff575f80fd5b84359350602085013592506040850135915061101d60608601610fa9565b905092959194509250565b5f8060408385031215611039575f80fd5b823591506020830135801515811461104f575f80fd5b809150509250929050565b5f6020828403121561106a575f80fd5b610b3c82610fa9565b634e487b7160e01b5f52601160045260245ffd5b8181038181111561109a5761109a611073565b92915050565b8082018082111561109a5761109a611073565b808202811582820484141761109a5761109a611073565b5f826110e457634e487b7160e01b5f52601260045260245ffd5b50049056fea26469706673582212200790e3f6a97751f10cb2ef2ae7f2ce069e6099c95bc11ebfd82425db337c069664736f6c63430008140033";

    public static final String FUNC_CFX_DECIMALS = "CFX_DECIMALS";

    public static final String FUNC_CHECKINLESSON = "checkInLesson";

    public static final String FUNC_COURSES = "courses";

    public static final String FUNC_CREATECOURSE = "createCourse";

    public static final String FUNC_GETCOURSEPRICECFX = "getCoursePriceCfx";

    public static final String FUNC_OWNER = "owner";

    public static final String FUNC_PURCHASECOURSE = "purchaseCourse";

    public static final String FUNC_REFUND = "refund";

    public static final String FUNC_REGULATOR = "regulator";

    public static final String FUNC_RENOUNCEOWNERSHIP = "renounceOwnership";

    public static final String FUNC_SETCOURSEACTIVE = "setCourseActive";

    public static final String FUNC_STUDENTCOURSES = "studentCourses";

    public static final String FUNC_TRANSFEROWNERSHIP = "transferOwnership";

    public static final Event COURSECREATED_EVENT = new Event("CourseCreated", 
            Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>(true) {}, new TypeReference<Address>(true) {}, new TypeReference<Uint256>() {}));
    ;

    public static final Event COURSEPURCHASED_EVENT = new Event("CoursePurchased", 
            Arrays.<TypeReference<?>>asList(new TypeReference<Address>(true) {}, new TypeReference<Uint256>(true) {}, new TypeReference<Uint256>() {}));
    ;

    public static final Event COURSESTATUSUPDATED_EVENT = new Event("CourseStatusUpdated", 
            Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>(true) {}, new TypeReference<Bool>() {}));
    ;

    public static final Event FUNDSRELEASED_EVENT = new Event("FundsReleased", 
            Arrays.<TypeReference<?>>asList(new TypeReference<Address>(true) {}, new TypeReference<Uint256>() {}));
    ;

    public static final Event LESSONCOMPLETED_EVENT = new Event("LessonCompleted", 
            Arrays.<TypeReference<?>>asList(new TypeReference<Address>(true) {}, new TypeReference<Uint256>(true) {}, new TypeReference<Uint256>() {}));
    ;

    public static final Event OWNERSHIPTRANSFERRED_EVENT = new Event("OwnershipTransferred", 
            Arrays.<TypeReference<?>>asList(new TypeReference<Address>(true) {}, new TypeReference<Address>(true) {}));
    ;

    public static final Event REFUNDISSUED_EVENT = new Event("RefundIssued", 
            Arrays.<TypeReference<?>>asList(new TypeReference<Address>(true) {}, new TypeReference<Uint256>(true) {}, new TypeReference<Uint256>() {}));
    ;

    @Deprecated
    protected PrepaidEducation(String contractAddress, Web3j web3j, Credentials credentials, BigInteger gasPrice, BigInteger gasLimit) {
        super(BINARY, contractAddress, web3j, credentials, gasPrice, gasLimit);
    }

    protected PrepaidEducation(String contractAddress, Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, credentials, contractGasProvider);
    }

    @Deprecated
    protected PrepaidEducation(String contractAddress, Web3j web3j, TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit) {
        super(BINARY, contractAddress, web3j, transactionManager, gasPrice, gasLimit);
    }

    protected PrepaidEducation(String contractAddress, Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, transactionManager, contractGasProvider);
    }

    public static List<CourseCreatedEventResponse> getCourseCreatedEvents(TransactionReceipt transactionReceipt) {
        List<Contract.EventValuesWithLog> valueList = staticExtractEventParametersWithLog(COURSECREATED_EVENT, transactionReceipt);
        ArrayList<CourseCreatedEventResponse> responses = new ArrayList<CourseCreatedEventResponse>(valueList.size());
        for (Contract.EventValuesWithLog eventValues : valueList) {
            CourseCreatedEventResponse typedResponse = new CourseCreatedEventResponse();
            typedResponse.log = eventValues.getLog();
            typedResponse.courseId = (BigInteger) eventValues.getIndexedValues().get(0).getValue();
            typedResponse.merchant = (String) eventValues.getIndexedValues().get(1).getValue();
            typedResponse.totalPrice = (BigInteger) eventValues.getNonIndexedValues().get(0).getValue();
            responses.add(typedResponse);
        }
        return responses;
    }

    public static CourseCreatedEventResponse getCourseCreatedEventFromLog(Log log) {
        Contract.EventValuesWithLog eventValues = staticExtractEventParametersWithLog(COURSECREATED_EVENT, log);
        CourseCreatedEventResponse typedResponse = new CourseCreatedEventResponse();
        typedResponse.log = log;
        typedResponse.courseId = (BigInteger) eventValues.getIndexedValues().get(0).getValue();
        typedResponse.merchant = (String) eventValues.getIndexedValues().get(1).getValue();
        typedResponse.totalPrice = (BigInteger) eventValues.getNonIndexedValues().get(0).getValue();
        return typedResponse;
    }

    public Flowable<CourseCreatedEventResponse> courseCreatedEventFlowable(EthFilter filter) {
        return web3j.ethLogFlowable(filter).map(log -> getCourseCreatedEventFromLog(log));
    }

    public Flowable<CourseCreatedEventResponse> courseCreatedEventFlowable(DefaultBlockParameter startBlock, DefaultBlockParameter endBlock) {
        EthFilter filter = new EthFilter(startBlock, endBlock, getContractAddress());
        filter.addSingleTopic(EventEncoder.encode(COURSECREATED_EVENT));
        return courseCreatedEventFlowable(filter);
    }

    public static List<CoursePurchasedEventResponse> getCoursePurchasedEvents(TransactionReceipt transactionReceipt) {
        List<Contract.EventValuesWithLog> valueList = staticExtractEventParametersWithLog(COURSEPURCHASED_EVENT, transactionReceipt);
        ArrayList<CoursePurchasedEventResponse> responses = new ArrayList<CoursePurchasedEventResponse>(valueList.size());
        for (Contract.EventValuesWithLog eventValues : valueList) {
            CoursePurchasedEventResponse typedResponse = new CoursePurchasedEventResponse();
            typedResponse.log = eventValues.getLog();
            typedResponse.student = (String) eventValues.getIndexedValues().get(0).getValue();
            typedResponse.courseId = (BigInteger) eventValues.getIndexedValues().get(1).getValue();
            typedResponse.amount = (BigInteger) eventValues.getNonIndexedValues().get(0).getValue();
            responses.add(typedResponse);
        }
        return responses;
    }

    public static CoursePurchasedEventResponse getCoursePurchasedEventFromLog(Log log) {
        Contract.EventValuesWithLog eventValues = staticExtractEventParametersWithLog(COURSEPURCHASED_EVENT, log);
        CoursePurchasedEventResponse typedResponse = new CoursePurchasedEventResponse();
        typedResponse.log = log;
        typedResponse.student = (String) eventValues.getIndexedValues().get(0).getValue();
        typedResponse.courseId = (BigInteger) eventValues.getIndexedValues().get(1).getValue();
        typedResponse.amount = (BigInteger) eventValues.getNonIndexedValues().get(0).getValue();
        return typedResponse;
    }

    public Flowable<CoursePurchasedEventResponse> coursePurchasedEventFlowable(EthFilter filter) {
        return web3j.ethLogFlowable(filter).map(log -> getCoursePurchasedEventFromLog(log));
    }

    public Flowable<CoursePurchasedEventResponse> coursePurchasedEventFlowable(DefaultBlockParameter startBlock, DefaultBlockParameter endBlock) {
        EthFilter filter = new EthFilter(startBlock, endBlock, getContractAddress());
        filter.addSingleTopic(EventEncoder.encode(COURSEPURCHASED_EVENT));
        return coursePurchasedEventFlowable(filter);
    }

    public static List<CourseStatusUpdatedEventResponse> getCourseStatusUpdatedEvents(TransactionReceipt transactionReceipt) {
        List<Contract.EventValuesWithLog> valueList = staticExtractEventParametersWithLog(COURSESTATUSUPDATED_EVENT, transactionReceipt);
        ArrayList<CourseStatusUpdatedEventResponse> responses = new ArrayList<CourseStatusUpdatedEventResponse>(valueList.size());
        for (Contract.EventValuesWithLog eventValues : valueList) {
            CourseStatusUpdatedEventResponse typedResponse = new CourseStatusUpdatedEventResponse();
            typedResponse.log = eventValues.getLog();
            typedResponse.courseId = (BigInteger) eventValues.getIndexedValues().get(0).getValue();
            typedResponse.isActive = (Boolean) eventValues.getNonIndexedValues().get(0).getValue();
            responses.add(typedResponse);
        }
        return responses;
    }

    public static CourseStatusUpdatedEventResponse getCourseStatusUpdatedEventFromLog(Log log) {
        Contract.EventValuesWithLog eventValues = staticExtractEventParametersWithLog(COURSESTATUSUPDATED_EVENT, log);
        CourseStatusUpdatedEventResponse typedResponse = new CourseStatusUpdatedEventResponse();
        typedResponse.log = log;
        typedResponse.courseId = (BigInteger) eventValues.getIndexedValues().get(0).getValue();
        typedResponse.isActive = (Boolean) eventValues.getNonIndexedValues().get(0).getValue();
        return typedResponse;
    }

    public Flowable<CourseStatusUpdatedEventResponse> courseStatusUpdatedEventFlowable(EthFilter filter) {
        return web3j.ethLogFlowable(filter).map(log -> getCourseStatusUpdatedEventFromLog(log));
    }

    public Flowable<CourseStatusUpdatedEventResponse> courseStatusUpdatedEventFlowable(DefaultBlockParameter startBlock, DefaultBlockParameter endBlock) {
        EthFilter filter = new EthFilter(startBlock, endBlock, getContractAddress());
        filter.addSingleTopic(EventEncoder.encode(COURSESTATUSUPDATED_EVENT));
        return courseStatusUpdatedEventFlowable(filter);
    }

    public static List<FundsReleasedEventResponse> getFundsReleasedEvents(TransactionReceipt transactionReceipt) {
        List<Contract.EventValuesWithLog> valueList = staticExtractEventParametersWithLog(FUNDSRELEASED_EVENT, transactionReceipt);
        ArrayList<FundsReleasedEventResponse> responses = new ArrayList<FundsReleasedEventResponse>(valueList.size());
        for (Contract.EventValuesWithLog eventValues : valueList) {
            FundsReleasedEventResponse typedResponse = new FundsReleasedEventResponse();
            typedResponse.log = eventValues.getLog();
            typedResponse.merchant = (String) eventValues.getIndexedValues().get(0).getValue();
            typedResponse.amount = (BigInteger) eventValues.getNonIndexedValues().get(0).getValue();
            responses.add(typedResponse);
        }
        return responses;
    }

    public static FundsReleasedEventResponse getFundsReleasedEventFromLog(Log log) {
        Contract.EventValuesWithLog eventValues = staticExtractEventParametersWithLog(FUNDSRELEASED_EVENT, log);
        FundsReleasedEventResponse typedResponse = new FundsReleasedEventResponse();
        typedResponse.log = log;
        typedResponse.merchant = (String) eventValues.getIndexedValues().get(0).getValue();
        typedResponse.amount = (BigInteger) eventValues.getNonIndexedValues().get(0).getValue();
        return typedResponse;
    }

    public Flowable<FundsReleasedEventResponse> fundsReleasedEventFlowable(EthFilter filter) {
        return web3j.ethLogFlowable(filter).map(log -> getFundsReleasedEventFromLog(log));
    }

    public Flowable<FundsReleasedEventResponse> fundsReleasedEventFlowable(DefaultBlockParameter startBlock, DefaultBlockParameter endBlock) {
        EthFilter filter = new EthFilter(startBlock, endBlock, getContractAddress());
        filter.addSingleTopic(EventEncoder.encode(FUNDSRELEASED_EVENT));
        return fundsReleasedEventFlowable(filter);
    }

    public static List<LessonCompletedEventResponse> getLessonCompletedEvents(TransactionReceipt transactionReceipt) {
        List<Contract.EventValuesWithLog> valueList = staticExtractEventParametersWithLog(LESSONCOMPLETED_EVENT, transactionReceipt);
        ArrayList<LessonCompletedEventResponse> responses = new ArrayList<LessonCompletedEventResponse>(valueList.size());
        for (Contract.EventValuesWithLog eventValues : valueList) {
            LessonCompletedEventResponse typedResponse = new LessonCompletedEventResponse();
            typedResponse.log = eventValues.getLog();
            typedResponse.student = (String) eventValues.getIndexedValues().get(0).getValue();
            typedResponse.courseId = (BigInteger) eventValues.getIndexedValues().get(1).getValue();
            typedResponse.lessonNumber = (BigInteger) eventValues.getNonIndexedValues().get(0).getValue();
            responses.add(typedResponse);
        }
        return responses;
    }

    public static LessonCompletedEventResponse getLessonCompletedEventFromLog(Log log) {
        Contract.EventValuesWithLog eventValues = staticExtractEventParametersWithLog(LESSONCOMPLETED_EVENT, log);
        LessonCompletedEventResponse typedResponse = new LessonCompletedEventResponse();
        typedResponse.log = log;
        typedResponse.student = (String) eventValues.getIndexedValues().get(0).getValue();
        typedResponse.courseId = (BigInteger) eventValues.getIndexedValues().get(1).getValue();
        typedResponse.lessonNumber = (BigInteger) eventValues.getNonIndexedValues().get(0).getValue();
        return typedResponse;
    }

    public Flowable<LessonCompletedEventResponse> lessonCompletedEventFlowable(EthFilter filter) {
        return web3j.ethLogFlowable(filter).map(log -> getLessonCompletedEventFromLog(log));
    }

    public Flowable<LessonCompletedEventResponse> lessonCompletedEventFlowable(DefaultBlockParameter startBlock, DefaultBlockParameter endBlock) {
        EthFilter filter = new EthFilter(startBlock, endBlock, getContractAddress());
        filter.addSingleTopic(EventEncoder.encode(LESSONCOMPLETED_EVENT));
        return lessonCompletedEventFlowable(filter);
    }

    public static List<OwnershipTransferredEventResponse> getOwnershipTransferredEvents(TransactionReceipt transactionReceipt) {
        List<Contract.EventValuesWithLog> valueList = staticExtractEventParametersWithLog(OWNERSHIPTRANSFERRED_EVENT, transactionReceipt);
        ArrayList<OwnershipTransferredEventResponse> responses = new ArrayList<OwnershipTransferredEventResponse>(valueList.size());
        for (Contract.EventValuesWithLog eventValues : valueList) {
            OwnershipTransferredEventResponse typedResponse = new OwnershipTransferredEventResponse();
            typedResponse.log = eventValues.getLog();
            typedResponse.previousOwner = (String) eventValues.getIndexedValues().get(0).getValue();
            typedResponse.newOwner = (String) eventValues.getIndexedValues().get(1).getValue();
            responses.add(typedResponse);
        }
        return responses;
    }

    public static OwnershipTransferredEventResponse getOwnershipTransferredEventFromLog(Log log) {
        Contract.EventValuesWithLog eventValues = staticExtractEventParametersWithLog(OWNERSHIPTRANSFERRED_EVENT, log);
        OwnershipTransferredEventResponse typedResponse = new OwnershipTransferredEventResponse();
        typedResponse.log = log;
        typedResponse.previousOwner = (String) eventValues.getIndexedValues().get(0).getValue();
        typedResponse.newOwner = (String) eventValues.getIndexedValues().get(1).getValue();
        return typedResponse;
    }

    public Flowable<OwnershipTransferredEventResponse> ownershipTransferredEventFlowable(EthFilter filter) {
        return web3j.ethLogFlowable(filter).map(log -> getOwnershipTransferredEventFromLog(log));
    }

    public Flowable<OwnershipTransferredEventResponse> ownershipTransferredEventFlowable(DefaultBlockParameter startBlock, DefaultBlockParameter endBlock) {
        EthFilter filter = new EthFilter(startBlock, endBlock, getContractAddress());
        filter.addSingleTopic(EventEncoder.encode(OWNERSHIPTRANSFERRED_EVENT));
        return ownershipTransferredEventFlowable(filter);
    }

    public static List<RefundIssuedEventResponse> getRefundIssuedEvents(TransactionReceipt transactionReceipt) {
        List<Contract.EventValuesWithLog> valueList = staticExtractEventParametersWithLog(REFUNDISSUED_EVENT, transactionReceipt);
        ArrayList<RefundIssuedEventResponse> responses = new ArrayList<RefundIssuedEventResponse>(valueList.size());
        for (Contract.EventValuesWithLog eventValues : valueList) {
            RefundIssuedEventResponse typedResponse = new RefundIssuedEventResponse();
            typedResponse.log = eventValues.getLog();
            typedResponse.student = (String) eventValues.getIndexedValues().get(0).getValue();
            typedResponse.courseId = (BigInteger) eventValues.getIndexedValues().get(1).getValue();
            typedResponse.amount = (BigInteger) eventValues.getNonIndexedValues().get(0).getValue();
            responses.add(typedResponse);
        }
        return responses;
    }

    public static RefundIssuedEventResponse getRefundIssuedEventFromLog(Log log) {
        Contract.EventValuesWithLog eventValues = staticExtractEventParametersWithLog(REFUNDISSUED_EVENT, log);
        RefundIssuedEventResponse typedResponse = new RefundIssuedEventResponse();
        typedResponse.log = log;
        typedResponse.student = (String) eventValues.getIndexedValues().get(0).getValue();
        typedResponse.courseId = (BigInteger) eventValues.getIndexedValues().get(1).getValue();
        typedResponse.amount = (BigInteger) eventValues.getNonIndexedValues().get(0).getValue();
        return typedResponse;
    }

    public Flowable<RefundIssuedEventResponse> refundIssuedEventFlowable(EthFilter filter) {
        return web3j.ethLogFlowable(filter).map(log -> getRefundIssuedEventFromLog(log));
    }

    public Flowable<RefundIssuedEventResponse> refundIssuedEventFlowable(DefaultBlockParameter startBlock, DefaultBlockParameter endBlock) {
        EthFilter filter = new EthFilter(startBlock, endBlock, getContractAddress());
        filter.addSingleTopic(EventEncoder.encode(REFUNDISSUED_EVENT));
        return refundIssuedEventFlowable(filter);
    }

    public RemoteFunctionCall<BigInteger> CFX_DECIMALS() {
        final Function function = new Function(FUNC_CFX_DECIMALS, 
                Arrays.<Type>asList(), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>() {}));
        return executeRemoteCallSingleValueReturn(function, BigInteger.class);
    }

    public RemoteFunctionCall<TransactionReceipt> checkInLesson(String _student, BigInteger _courseId) {
        final Function function = new Function(
                FUNC_CHECKINLESSON, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, _student), 
                new org.web3j.abi.datatypes.generated.Uint256(_courseId)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<Tuple6<BigInteger, BigInteger, BigInteger, BigInteger, String, Boolean>> courses(BigInteger param0) {
        final Function function = new Function(FUNC_COURSES, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(param0)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>() {}, new TypeReference<Uint256>() {}, new TypeReference<Uint256>() {}, new TypeReference<Uint256>() {}, new TypeReference<Address>() {}, new TypeReference<Bool>() {}));
        return new RemoteFunctionCall<Tuple6<BigInteger, BigInteger, BigInteger, BigInteger, String, Boolean>>(function,
                new Callable<Tuple6<BigInteger, BigInteger, BigInteger, BigInteger, String, Boolean>>() {
                    @Override
                    public Tuple6<BigInteger, BigInteger, BigInteger, BigInteger, String, Boolean> call() throws Exception {
                        List<Type> results = executeCallMultipleValueReturn(function);
                        return new Tuple6<BigInteger, BigInteger, BigInteger, BigInteger, String, Boolean>(
                                (BigInteger) results.get(0).getValue(), 
                                (BigInteger) results.get(1).getValue(), 
                                (BigInteger) results.get(2).getValue(), 
                                (BigInteger) results.get(3).getValue(), 
                                (String) results.get(4).getValue(), 
                                (Boolean) results.get(5).getValue());
                    }
                });
    }

    public RemoteFunctionCall<TransactionReceipt> createCourse(BigInteger _courseId, BigInteger _totalLessons, BigInteger _totalPriceCfx, String _merchant) {
        final Function function = new Function(
                FUNC_CREATECOURSE, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(_courseId), 
                new org.web3j.abi.datatypes.generated.Uint256(_totalLessons), 
                new org.web3j.abi.datatypes.generated.Uint256(_totalPriceCfx), 
                new org.web3j.abi.datatypes.Address(160, _merchant)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<BigInteger> getCoursePriceCfx(BigInteger _courseId) {
        final Function function = new Function(FUNC_GETCOURSEPRICECFX, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(_courseId)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>() {}));
        return executeRemoteCallSingleValueReturn(function, BigInteger.class);
    }

    public RemoteFunctionCall<String> owner() {
        final Function function = new Function(FUNC_OWNER, 
                Arrays.<Type>asList(), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Address>() {}));
        return executeRemoteCallSingleValueReturn(function, String.class);
    }

    public RemoteFunctionCall<TransactionReceipt> purchaseCourse(BigInteger _courseId, BigInteger weiValue) {
        final Function function = new Function(
                FUNC_PURCHASECOURSE, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(_courseId)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function, weiValue);
    }

    public RemoteFunctionCall<TransactionReceipt> refund(BigInteger _courseId) {
        final Function function = new Function(
                FUNC_REFUND, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(_courseId)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<String> regulator() {
        final Function function = new Function(FUNC_REGULATOR, 
                Arrays.<Type>asList(), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Address>() {}));
        return executeRemoteCallSingleValueReturn(function, String.class);
    }

    public RemoteFunctionCall<TransactionReceipt> renounceOwnership() {
        final Function function = new Function(
                FUNC_RENOUNCEOWNERSHIP, 
                Arrays.<Type>asList(), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<TransactionReceipt> setCourseActive(BigInteger _courseId, Boolean _active) {
        final Function function = new Function(
                FUNC_SETCOURSEACTIVE, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(_courseId), 
                new org.web3j.abi.datatypes.Bool(_active)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<Tuple6<BigInteger, BigInteger, BigInteger, BigInteger, Boolean, BigInteger>> studentCourses(String param0, BigInteger param1) {
        final Function function = new Function(FUNC_STUDENTCOURSES, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, param0), 
                new org.web3j.abi.datatypes.generated.Uint256(param1)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>() {}, new TypeReference<Uint256>() {}, new TypeReference<Uint256>() {}, new TypeReference<Uint256>() {}, new TypeReference<Bool>() {}, new TypeReference<Uint256>() {}));
        return new RemoteFunctionCall<Tuple6<BigInteger, BigInteger, BigInteger, BigInteger, Boolean, BigInteger>>(function,
                new Callable<Tuple6<BigInteger, BigInteger, BigInteger, BigInteger, Boolean, BigInteger>>() {
                    @Override
                    public Tuple6<BigInteger, BigInteger, BigInteger, BigInteger, Boolean, BigInteger> call() throws Exception {
                        List<Type> results = executeCallMultipleValueReturn(function);
                        return new Tuple6<BigInteger, BigInteger, BigInteger, BigInteger, Boolean, BigInteger>(
                                (BigInteger) results.get(0).getValue(), 
                                (BigInteger) results.get(1).getValue(), 
                                (BigInteger) results.get(2).getValue(), 
                                (BigInteger) results.get(3).getValue(), 
                                (Boolean) results.get(4).getValue(), 
                                (BigInteger) results.get(5).getValue());
                    }
                });
    }

    public RemoteFunctionCall<TransactionReceipt> transferOwnership(String newOwner) {
        final Function function = new Function(
                FUNC_TRANSFEROWNERSHIP, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, newOwner)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    @Deprecated
    public static PrepaidEducation load(String contractAddress, Web3j web3j, Credentials credentials, BigInteger gasPrice, BigInteger gasLimit) {
        return new PrepaidEducation(contractAddress, web3j, credentials, gasPrice, gasLimit);
    }

    @Deprecated
    public static PrepaidEducation load(String contractAddress, Web3j web3j, TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit) {
        return new PrepaidEducation(contractAddress, web3j, transactionManager, gasPrice, gasLimit);
    }

    public static PrepaidEducation load(String contractAddress, Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        return new PrepaidEducation(contractAddress, web3j, credentials, contractGasProvider);
    }

    public static PrepaidEducation load(String contractAddress, Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        return new PrepaidEducation(contractAddress, web3j, transactionManager, contractGasProvider);
    }

    public static RemoteCall<PrepaidEducation> deploy(Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider, String _regulator) {
        String encodedConstructor = FunctionEncoder.encodeConstructor(Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, _regulator)));
        return deployRemoteCall(PrepaidEducation.class, web3j, credentials, contractGasProvider, BINARY, encodedConstructor);
    }

    public static RemoteCall<PrepaidEducation> deploy(Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider, String _regulator) {
        String encodedConstructor = FunctionEncoder.encodeConstructor(Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, _regulator)));
        return deployRemoteCall(PrepaidEducation.class, web3j, transactionManager, contractGasProvider, BINARY, encodedConstructor);
    }

    @Deprecated
    public static RemoteCall<PrepaidEducation> deploy(Web3j web3j, Credentials credentials, BigInteger gasPrice, BigInteger gasLimit, String _regulator) {
        String encodedConstructor = FunctionEncoder.encodeConstructor(Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, _regulator)));
        return deployRemoteCall(PrepaidEducation.class, web3j, credentials, gasPrice, gasLimit, BINARY, encodedConstructor);
    }

    @Deprecated
    public static RemoteCall<PrepaidEducation> deploy(Web3j web3j, TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit, String _regulator) {
        String encodedConstructor = FunctionEncoder.encodeConstructor(Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, _regulator)));
        return deployRemoteCall(PrepaidEducation.class, web3j, transactionManager, gasPrice, gasLimit, BINARY, encodedConstructor);
    }

    public static class CourseCreatedEventResponse extends BaseEventResponse {
        public BigInteger courseId;

        public String merchant;

        public BigInteger totalPrice;
    }

    public static class CoursePurchasedEventResponse extends BaseEventResponse {
        public String student;

        public BigInteger courseId;

        public BigInteger amount;
    }

    public static class CourseStatusUpdatedEventResponse extends BaseEventResponse {
        public BigInteger courseId;

        public Boolean isActive;
    }

    public static class FundsReleasedEventResponse extends BaseEventResponse {
        public String merchant;

        public BigInteger amount;
    }

    public static class LessonCompletedEventResponse extends BaseEventResponse {
        public String student;

        public BigInteger courseId;

        public BigInteger lessonNumber;
    }

    public static class OwnershipTransferredEventResponse extends BaseEventResponse {
        public String previousOwner;

        public String newOwner;
    }

    public static class RefundIssuedEventResponse extends BaseEventResponse {
        public String student;

        public BigInteger courseId;

        public BigInteger amount;
    }
}
