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
import org.web3j.tuples.generated.Tuple5;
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
    public static final String BINARY = "0x608060405234801561000f575f80fd5b50604051610fe3380380610fe383398101604081905261002e916100d6565b6100373361006c565b60018055600280546001600160a01b039384166001600160a01b03199182161790915560038054929093169116179055610107565b5f80546001600160a01b038381166001600160a01b0319831681178455604051919092169283917f8be0079c531659141344cd1fd0a4f28419497f9722a3daafe3b4186f6b6457e09190a35050565b80516001600160a01b03811681146100d1575f80fd5b919050565b5f80604083850312156100e7575f80fd5b6100f0836100bb565b91506100fe602084016100bb565b90509250929050565b610ecf806101145f395ff3fe6080604052600436106100bf575f3560e01c8063a5ff76511161007c578063cd13193811610057578063cd13193814610248578063dd8fee141461025b578063f2fde38b1461027a578063fd95cc5114610299575f80fd5b8063a5ff7651146101eb578063bb07c8ec1461020a578063bf8a374a14610229575f80fd5b8063278ecde1146100c357806341262206146100e4578063715018a6146101125780637176f16f146101265780638da5cb5b1461014557806396f979d214610175575b5f80fd5b3480156100ce575f80fd5b506100e26100dd366004610d87565b610324565b005b3480156100ef575f80fd5b506100ff670de0b6b3a764000081565b6040519081526020015b60405180910390f35b34801561011d575f80fd5b506100e26104c9565b348015610131575f80fd5b506100e2610140366004610db9565b6104dc565b348015610150575f80fd5b505f546001600160a01b03165b6040516001600160a01b039091168152602001610109565b348015610180575f80fd5b506101c161018f366004610d87565b600460208190525f91825260409091208054600182015460028301546003840154939094015491939092909160ff1685565b6040805195865260208601949094529284019190915260608301521515608082015260a001610109565b3480156101f6575f80fd5b5060025461015d906001600160a01b031681565b348015610215575f80fd5b506100e2610224366004610de1565b61079a565b348015610234575f80fd5b506100ff610243366004610d87565b61095b565b6100e2610256366004610d87565b610a08565b348015610266575f80fd5b5060035461015d906001600160a01b031681565b348015610285575f80fd5b506100e2610294366004610e0a565b610c10565b3480156102a4575f80fd5b506102f56102b3366004610db9565b600560208181525f9384526040808520909152918352912080546001820154600283015460038401546004850154949095015492949193909260ff9091169086565b6040805196875260208701959095529385019290925260608401521515608083015260a082015260c001610109565b61032c610c86565b335f9081526005602090815260408083208484529091529020600481015460ff1661038b5760405162461bcd60e51b815260206004820152600a6024820152694e6f742061637469766560b01b60448201526064015b60405180910390fd5b5f816003015482600201546103a09190610e37565b90505f81116103e85760405162461bcd60e51b8152602060048201526014602482015273139bc81c99599d5b9918589b1948185b5bdd5b9d60621b6044820152606401610382565b60048201805460ff19169055600282015460038301556040515f90339083908381818185875af1925050503d805f811461043d576040519150601f19603f3d011682016040523d82523d5f602084013e610442565b606091505b50509050806104835760405162461bcd60e51b815260206004820152600d60248201526c1499599d5b990819985a5b1959609a1b6044820152606401610382565b604051828152849033907f93c496f36ecab5f5583f216646cac3acb12a63aeacddb1a9251ceb81f0ee36e79060200160405180910390a35050506104c660018055565b50565b6104d1610cdf565b6104da5f610d38565b565b6104e4610cdf565b6104ec610c86565b6001600160a01b0382165f9081526005602090815260408083208484528252808320600480845293829020825160a08101845281548152600182015494810194909452600281015492840192909252600382015460608401529083015460ff90811615156080840152928101549092166105a85760405162461bcd60e51b815260206004820152601960248201527f4e6f7420656e726f6c6c6564206f722063616e63656c6c6564000000000000006044820152606401610382565b80604001518260010154106105f75760405162461bcd60e51b8152602060048201526015602482015274105b1b081b195cdcdbdb9cc818dbdb5c1b195d1959605a1b6044820152606401610382565b6001826001015f82825461060b9190610e50565b90915550506060810151604082015160018401540361064757826003015483600201546106389190610e37565b60048401805460ff1916905590505b80836003015f82825461065a9190610e50565b90915550506002546040515f916001600160a01b03169083908381818185875af1925050503d805f81146106a9576040519150601f19603f3d011682016040523d82523d5f602084013e6106ae565b606091505b50509050806106ff5760405162461bcd60e51b815260206004820152601b60248201527f5472616e7366657220746f206d65726368616e74206661696c656400000000006044820152606401610382565b84866001600160a01b03167f704a6d8e51cc37a7f29761caf0e68952c4a89bc8a854c7715c45f496b9b44d3c866001015460405161073f91815260200190565b60405180910390a36002546040518381526001600160a01b03909116907f221c08a06b07a64803b3787861a3f276212fcccb51c2e6234077a9b8cb13047a9060200160405180910390a25050505061079660018055565b5050565b6107a2610cdf565b5f83815260046020526040902054156107f55760405162461bcd60e51b8152602060048201526015602482015274436f7572736520616c72656164792065786973747360581b6044820152606401610382565b5f821161083a5760405162461bcd60e51b815260206004820152601360248201527204c6573736f6e73206d757374206265203e203606c1b6044820152606401610382565b5f811161087d5760405162461bcd60e51b815260206004820152601160248201527005072696365206d757374206265203e203607c1b6044820152606401610382565b5f610890670de0b6b3a764000083610e63565b9050816108a5670de0b6b3a764000083610e7a565b146108e35760405162461bcd60e51b815260206004820152600e60248201526d5072696365206f766572666c6f7760901b6044820152606401610382565b5f6108ee8483610e7a565b6040805160a0810182528781526020808201958652818301978852606082019384526001608083018181525f9a8b5260049283905293909920915182559451978101979097559451600287015551600386015550915192909101805460ff19169215159290921790915550565b5f818152600460208181526040808420815160a0810183528154808252600183015494820194909452600282015492810192909252600381015460608301529092015460ff161515608083015282036109e95760405162461bcd60e51b815260206004820152601060248201526f10dbdd5c9cd9481b9bdd08199bdd5b9960821b6044820152606401610382565b670de0b6b3a76400008160200151610a019190610e7a565b9392505050565b610a10610c86565b5f81815260046020818152604092839020835160a081018552815481526001820154928101929092526002810154938201939093526003830154606082015291015460ff16151560808201819052610a9e5760405162461bcd60e51b8152602060048201526011602482015270436f75727365206e6f742061637469766560781b6044820152606401610382565b335f90815260056020908152604080832085845290915290206004015460ff1615610afe5760405162461bcd60e51b815260206004820152601060248201526f105b1c9958591e48195b9c9bdb1b195960821b6044820152606401610382565b80602001513414610b515760405162461bcd60e51b815260206004820152601960248201527f496e636f72726563742043465820616d6f756e742073656e74000000000000006044820152606401610382565b6040805160c0810182528381525f602080830182815234848601818152606086018581526001608088018181524260a08a0190815233808a526005808a528c8b208f8c528a52998c90209a518b559651928a01929092559251600289015590516003880155905160048701805460ff1916911515919091179055519490930193909355925190815284927f4b71ef6d807a9a201a6f28d104a403722af74f85b8f2042a8d152bd2a78f5586910160405180910390a3506104c660018055565b610c18610cdf565b6001600160a01b038116610c7d5760405162461bcd60e51b815260206004820152602660248201527f4f776e61626c653a206e6577206f776e657220697320746865207a65726f206160448201526564647265737360d01b6064820152608401610382565b6104c681610d38565b600260015403610cd85760405162461bcd60e51b815260206004820152601f60248201527f5265656e7472616e637947756172643a207265656e7472616e742063616c6c006044820152606401610382565b6002600155565b5f546001600160a01b031633146104da5760405162461bcd60e51b815260206004820181905260248201527f4f776e61626c653a2063616c6c6572206973206e6f7420746865206f776e65726044820152606401610382565b5f80546001600160a01b038381166001600160a01b0319831681178455604051919092169283917f8be0079c531659141344cd1fd0a4f28419497f9722a3daafe3b4186f6b6457e09190a35050565b5f60208284031215610d97575f80fd5b5035919050565b80356001600160a01b0381168114610db4575f80fd5b919050565b5f8060408385031215610dca575f80fd5b610dd383610d9e565b946020939093013593505050565b5f805f60608486031215610df3575f80fd5b505081359360208301359350604090920135919050565b5f60208284031215610e1a575f80fd5b610a0182610d9e565b634e487b7160e01b5f52601160045260245ffd5b81810381811115610e4a57610e4a610e23565b92915050565b80820180821115610e4a57610e4a610e23565b8082028115828204841417610e4a57610e4a610e23565b5f82610e9457634e487b7160e01b5f52601260045260245ffd5b50049056fea2646970667358221220230e6521d4eb2e06f05a59cf24a12de6b0e15ddc18fb20761f54a747b60905f264736f6c63430008140033";

    public static final String FUNC_CFX_DECIMALS = "CFX_DECIMALS";

    public static final String FUNC_CHECKINLESSON = "checkInLesson";

    public static final String FUNC_COURSES = "courses";

    public static final String FUNC_CREATECOURSE = "createCourse";

    public static final String FUNC_GETCOURSEPRICECFX = "getCoursePriceCfx";

    public static final String FUNC_MERCHANT = "merchant";

    public static final String FUNC_OWNER = "owner";

    public static final String FUNC_PURCHASECOURSE = "purchaseCourse";

    public static final String FUNC_REFUND = "refund";

    public static final String FUNC_REGULATOR = "regulator";

    public static final String FUNC_RENOUNCEOWNERSHIP = "renounceOwnership";

    public static final String FUNC_STUDENTCOURSES = "studentCourses";

    public static final String FUNC_TRANSFEROWNERSHIP = "transferOwnership";

    public static final Event COURSEPURCHASED_EVENT = new Event("CoursePurchased", 
            Arrays.<TypeReference<?>>asList(new TypeReference<Address>(true) {}, new TypeReference<Uint256>(true) {}, new TypeReference<Uint256>() {}));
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

    public RemoteFunctionCall<Tuple5<BigInteger, BigInteger, BigInteger, BigInteger, Boolean>> courses(BigInteger param0) {
        final Function function = new Function(FUNC_COURSES, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(param0)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>() {}, new TypeReference<Uint256>() {}, new TypeReference<Uint256>() {}, new TypeReference<Uint256>() {}, new TypeReference<Bool>() {}));
        return new RemoteFunctionCall<Tuple5<BigInteger, BigInteger, BigInteger, BigInteger, Boolean>>(function,
                new Callable<Tuple5<BigInteger, BigInteger, BigInteger, BigInteger, Boolean>>() {
                    @Override
                    public Tuple5<BigInteger, BigInteger, BigInteger, BigInteger, Boolean> call() throws Exception {
                        List<Type> results = executeCallMultipleValueReturn(function);
                        return new Tuple5<BigInteger, BigInteger, BigInteger, BigInteger, Boolean>(
                                (BigInteger) results.get(0).getValue(), 
                                (BigInteger) results.get(1).getValue(), 
                                (BigInteger) results.get(2).getValue(), 
                                (BigInteger) results.get(3).getValue(), 
                                (Boolean) results.get(4).getValue());
                    }
                });
    }

    public RemoteFunctionCall<TransactionReceipt> createCourse(BigInteger _courseId, BigInteger _totalLessons, BigInteger _totalPriceCfx) {
        final Function function = new Function(
                FUNC_CREATECOURSE, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(_courseId), 
                new org.web3j.abi.datatypes.generated.Uint256(_totalLessons), 
                new org.web3j.abi.datatypes.generated.Uint256(_totalPriceCfx)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<BigInteger> getCoursePriceCfx(BigInteger _courseId) {
        final Function function = new Function(FUNC_GETCOURSEPRICECFX, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(_courseId)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>() {}));
        return executeRemoteCallSingleValueReturn(function, BigInteger.class);
    }

    public RemoteFunctionCall<String> merchant() {
        final Function function = new Function(FUNC_MERCHANT, 
                Arrays.<Type>asList(), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Address>() {}));
        return executeRemoteCallSingleValueReturn(function, String.class);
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

    public static RemoteCall<PrepaidEducation> deploy(Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider, String _merchant, String _regulator) {
        String encodedConstructor = FunctionEncoder.encodeConstructor(Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, _merchant), 
                new org.web3j.abi.datatypes.Address(160, _regulator)));
        return deployRemoteCall(PrepaidEducation.class, web3j, credentials, contractGasProvider, BINARY, encodedConstructor);
    }

    public static RemoteCall<PrepaidEducation> deploy(Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider, String _merchant, String _regulator) {
        String encodedConstructor = FunctionEncoder.encodeConstructor(Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, _merchant), 
                new org.web3j.abi.datatypes.Address(160, _regulator)));
        return deployRemoteCall(PrepaidEducation.class, web3j, transactionManager, contractGasProvider, BINARY, encodedConstructor);
    }

    @Deprecated
    public static RemoteCall<PrepaidEducation> deploy(Web3j web3j, Credentials credentials, BigInteger gasPrice, BigInteger gasLimit, String _merchant, String _regulator) {
        String encodedConstructor = FunctionEncoder.encodeConstructor(Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, _merchant), 
                new org.web3j.abi.datatypes.Address(160, _regulator)));
        return deployRemoteCall(PrepaidEducation.class, web3j, credentials, gasPrice, gasLimit, BINARY, encodedConstructor);
    }

    @Deprecated
    public static RemoteCall<PrepaidEducation> deploy(Web3j web3j, TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit, String _merchant, String _regulator) {
        String encodedConstructor = FunctionEncoder.encodeConstructor(Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, _merchant), 
                new org.web3j.abi.datatypes.Address(160, _regulator)));
        return deployRemoteCall(PrepaidEducation.class, web3j, transactionManager, gasPrice, gasLimit, BINARY, encodedConstructor);
    }

    public static class CoursePurchasedEventResponse extends BaseEventResponse {
        public String student;

        public BigInteger courseId;

        public BigInteger amount;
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
